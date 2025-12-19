-- Enable UUID extension
create extension if not exists "uuid-ossp";

-- 1. USERS (Public Profiles)
create table public.users (
  id uuid references auth.users not null primary key,
  email text,
  name text,
  role text default 'member' check (role in ('admin', 'member')),
  total_points int default 0,
  weekly_points int default 0,
  avatar_url text, -- Custom PFP
  current_streak int default 0,
  last_activity_date date,
  created_at timestamp with time zone default timezone('utc'::text, now()) not null
);

-- Secure the users table
alter table public.users enable row level security;

create policy "Users can view all profiles" on public.users
  for select using (true);

create policy "Users can update their own profile" on public.users
  for update using (auth.uid() = id);

-- 2. CATEGORIES (Admin managed)
create table public.categories (
  id uuid default uuid_generate_v4() primary key,
  name text not null,
  points int not null default 10,
  active boolean default true,
  created_at timestamp with time zone default timezone('utc'::text, now()) not null
);

alter table public.categories enable row level security;

create policy "Everyone can view active categories" on public.categories
  for select using (true);

create policy "Only admins can insert/update/delete categories" on public.categories
  for all using (
    exists (
      select 1 from public.users
      where users.id = auth.uid() and users.role = 'admin'
    )
  );

-- 3. TASKS (Work Log)
create table public.tasks (
  id uuid default uuid_generate_v4() primary key,
  user_id uuid references public.users(id) not null,
  category_id uuid references public.categories(id) not null,
  description text,
  image_url text, -- Supabase Storage URL
  points_at_that_time int not null default 0,
  created_at timestamp with time zone default timezone('utc'::text, now()) not null
);

alter table public.tasks enable row level security;

create policy "Users can view all tasks" on public.tasks
  for select using (true);

create policy "Users can insert their own tasks" on public.tasks
  for insert with check (auth.uid() = user_id);

-- 4. BADGES
create table public.badges (
  id uuid default uuid_generate_v4() primary key,
  name text not null,
  condition text,
  icon_url text,
  created_at timestamp with time zone default timezone('utc'::text, now()) not null
);

alter table public.badges enable row level security;

create policy "Everyone can view badges" on public.badges
  for select using (true);

create policy "Only admins can manage badges" on public.badges
  for all using (
    exists (
      select 1 from public.users
      where users.id = auth.uid() and users.role = 'admin'
    )
  );

-- 5. USER_BADGES
create table public.user_badges (
  id uuid default uuid_generate_v4() primary key,
  user_id uuid references public.users(id) not null,
  badge_id uuid references public.badges(id) not null,
  awarded_at timestamp with time zone default timezone('utc'::text, now()) not null,
  unique(user_id, badge_id)
);

alter table public.user_badges enable row level security;

create policy "Everyone can view user badges" on public.user_badges
  for select using (true);

-- --- AUTOMATION & TRIGGERS ---

-- Function to handle new user signup
create or replace function public.handle_new_user()
returns trigger as $$
begin
  insert into public.users (id, email, name, role)
  values (new.id, new.email, new.raw_user_meta_data->>'name', 'member');
  return new;
end;
$$ language plpgsql security definer;

-- Trigger for new user signup
create trigger on_auth_user_created
  after insert on auth.users
  for each row execute procedure public.handle_new_user();


-- Function to Calculate Points on Task Submission
create or replace function public.handle_new_task()
returns trigger as $$
declare
  category_points int;
begin
  -- Get current points for the category
  select points into category_points from public.categories where id = new.category_id;
  
  -- Update the task with the points value at this time
  new.points_at_that_time := category_points;
  
  -- Update User Points
  update public.users
  set 
    total_points = total_points + category_points,
    weekly_points = weekly_points + category_points
  where id = new.user_id;
  
  return new;
end;
$$ language plpgsql security definer;

-- Trigger before insert to set points (Actually, better BEFORE insert to set points_at_that_time, 
-- but we need to update User AFTER) -> Let's split or use one.
-- Refined: BEFORE INSERT to set 'points_at_that_time'. AFTER INSERT to update user totals.

create or replace function public.set_task_points()
returns trigger as $$
declare
  category_points int;
begin
  select points into category_points from public.categories where id = new.category_id;
  new.points_at_that_time := category_points;
  return new;
end;
$$ language plpgsql;

create trigger before_task_insert
  before insert on public.tasks
  for each row execute procedure public.set_task_points();

create or replace function public.update_user_stats()
returns trigger as $$
declare
  task_date date;
  user_last_date date;
begin
  task_date := new.created_at::date;
  select last_activity_date into user_last_date from public.users where id = new.user_id;

  update public.users
  set 
    total_points = total_points + new.points_at_that_time,
    weekly_points = weekly_points + new.points_at_that_time,
    current_streak = case 
        when user_last_date = task_date - interval '1 day' then current_streak + 1
        when user_last_date = task_date then current_streak
        else 1
    end,
    last_activity_date = task_date
  where id = new.user_id;
  return new;
end;
$$ language plpgsql security definer;

create trigger after_task_insert
  after insert on public.tasks
  for each row execute procedure public.update_user_stats();

-- Activity Heatmap RPC
create or replace function get_user_activity(target_user_id uuid)
returns table (activity_date date, task_count bigint) as $$
begin
  return query
  select 
    created_at::date as activity_date,
    count(*) as task_count
  from public.tasks
  where user_id = target_user_id
  and created_at > (now() - interval '365 days')
  group by created_at::date
  order by activity_date;
end;
$$ language plpgsql;

-- Function for Admin Recalculation (Optional, good to have)
create or replace function recalculate_all_points()
returns void as $$
begin
  -- Logic to reset points and sum up from tasks
  -- This is complex, leaving placeholder for now.
end;
$$ language plpgsql;

-- Seed Data (Categories)
insert into public.categories (name, points) values
('Learning', 10),
('Coding', 15),
('Project Work', 20),
('Problem Solving', 25),
('Research', 10),
('Discipline / Fitness', 5);
